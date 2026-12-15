import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MasterdatamanagementComponent } from './masterdatamanagement.component';

describe('MasterdatamanagementComponent', () => {
  let component: MasterdatamanagementComponent;
  let fixture: ComponentFixture<MasterdatamanagementComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MasterdatamanagementComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MasterdatamanagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
