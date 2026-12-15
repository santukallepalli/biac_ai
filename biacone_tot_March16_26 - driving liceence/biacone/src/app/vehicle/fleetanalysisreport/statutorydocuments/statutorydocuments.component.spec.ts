import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { StatutorydocumentsComponent } from './statutorydocuments.component';

describe('StatutorydocumentsComponent', () => {
  let component: StatutorydocumentsComponent;
  let fixture: ComponentFixture<StatutorydocumentsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ StatutorydocumentsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StatutorydocumentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
