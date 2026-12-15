import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassgenerationListComponent } from './passgeneration-list.component';

describe('PassgenerationListComponent', () => {
  let component: PassgenerationListComponent;
  let fixture: ComponentFixture<PassgenerationListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassgenerationListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassgenerationListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
