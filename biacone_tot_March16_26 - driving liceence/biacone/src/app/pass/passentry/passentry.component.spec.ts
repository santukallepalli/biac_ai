import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassentryComponent } from './passentry.component';

describe('PassentryComponent', () => {
  let component: PassentryComponent;
  let fixture: ComponentFixture<PassentryComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassentryComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassentryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
